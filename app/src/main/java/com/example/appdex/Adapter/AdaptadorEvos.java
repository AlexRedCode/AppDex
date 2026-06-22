package com.example.appdex.Adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.example.appdex.Model.EvoItem;
import com.example.appdex.R;

import java.util.List;

public class AdaptadorEvos extends ArrayAdapter<EvoItem> {
    Activity context;

    public AdaptadorEvos(Activity context, List<EvoItem> evos) {
        super(context, 0, evos);
        this.context=context;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_evo, parent, false);
        }

        EvoItem e = getItem(position);


        ImageView imgEvo = convertView.findViewById(R.id.imgEvo);
        TextView txtEvo = convertView.findViewById(R.id.txtEvo);

        ImageView imgPreEvo = convertView.findViewById(R.id.imgPreEvo);
        Glide.with(context).load(e.getImgPreEvo()).into(imgPreEvo);

        TextView txtPreEvo = convertView.findViewById(R.id.txtPreEvo);
        txtPreEvo.setText(e.getFrom());

        ImageView imgMetodo = convertView.findViewById(R.id.imgMetodo);
        TextView txtMetodo = convertView.findViewById(R.id.txtMetodo);

        System.out.println("IMG PREV.EVO: "+e.getImgPreEvo());
        System.out.println("IMG EVO: "+e.getImgEvo());
        System.out.println("IMG METHOD: "+e.getImgObj());

        if (e.getImgPreEvo() != null){
            Glide.with(context).load(e.getImgPreEvo()).into(imgPreEvo);
            txtPreEvo.setText(e.getFrom().toUpperCase());
        }

        if (e.getImgEvo() != null){
            Glide.with(context).load(e.getImgEvo()).into(imgEvo);
            txtEvo.setText(e.getTo().toUpperCase());
        }
        if (e.getImgObj() != null) {

            Glide.with(context).load(e.getImgObj()).into(imgMetodo);
            imgMetodo.setVisibility(View.VISIBLE);

        }
        else{
            imgMetodo.setVisibility(View.GONE);
        }
        String metodo = e.getMethod().toUpperCase();
        txtMetodo.setText(metodo.replace("-"," \n"));
        if(e.getMethod().equalsIgnoreCase("level-up")){
            txtMetodo.setText(metodo.replace("-"," ")+" + FRIENDSHIP");
        }

        return convertView;
    }
}

